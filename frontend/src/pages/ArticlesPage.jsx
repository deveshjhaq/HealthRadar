import React, { useState, useEffect } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import axios from 'axios';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Badge } from '@/components/ui/badge';
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from '@/components/ui/select';
import { API } from '@/App';
import { Stethoscope, FileText, Eye, Calendar, User, ArrowLeft, Clock } from 'lucide-react';

const ArticlesPage = () => {
  const navigate = useNavigate();
  const { id } = useParams();
  const [articles, setArticles] = useState([]);
  const [article, setArticle] = useState(null);
  const [loading, setLoading] = useState(true);
  const [categoryFilter, setCategoryFilter] = useState('all');

  const categories = [
    'All Categories',
    'Nutrition',
    'Fitness & Exercise',
    'Mental Health',
    'Disease Prevention',
    "Women's Health",
    "Men's Health",
    "Children's Health",
    'Senior Health',
    'Lifestyle',
    'Medical Research',
    'Alternative Medicine',
    'First Aid'
  ];

  useEffect(() => {
    if (id) {
      fetchArticle();
    } else {
      fetchArticles();
    }
  }, [id, categoryFilter]);

  const fetchArticles = async () => {
    try {
      setLoading(true);
      const category = categoryFilter === 'all' || categoryFilter === 'All Categories' ? null : categoryFilter;
      const response = await axios.get(`${API}/articles${category ? `?category=${category}` : ''}`);
      setArticles(response.data);
    } catch (error) {
      console.error('Failed to fetch articles:', error);
    } finally {
      setLoading(false);
    }
  };

  const fetchArticle = async () => {
    try {
      setLoading(true);
      const response = await axios.get(`${API}/articles/${id}`);
      setArticle(response.data);
    } catch (error) {
      console.error('Failed to fetch article:', error);
    } finally {
      setLoading(false);
    }
  };

  // Single Article View
  if (id && article) {
    return (
      <div className=\"min-h-screen bg-gray-50\">
        <header className=\"bg-white border-b border-gray-100 sticky top-0 z-50 shadow-sm\">
          <div className=\"max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-4\">
            <div className=\"flex items-center justify-between\">
              <div className=\"flex items-center space-x-2 cursor-pointer\" onClick={() => navigate('/')}>
                <div className=\"w-10 h-10 bg-blue-600 rounded-lg flex items-center justify-center\">
                  <Stethoscope className=\"w-6 h-6 text-white\" />
                </div>
                <span className=\"text-2xl font-bold text-gray-900\">HealthRadar</span>
              </div>
              <Button variant=\"outline\" onClick={() => navigate('/articles')}>
                <ArrowLeft className=\"w-4 h-4 mr-2\" />
                All Articles
              </Button>
            </div>
          </div>
        </header>

        <div className=\"max-w-4xl mx-auto px-4 sm:px-6 lg:px-8 py-12\">
          <article>
            {/* Category & Date */}
            <div className=\"flex items-center space-x-3 mb-4\">
              <Badge className=\"capitalize\">{article.category}</Badge>
              <span className=\"text-sm text-gray-500\">
                {new Date(article.published_at || article.created_at).toLocaleDateString('en-US', { 
                  month: 'long', day: 'numeric', year: 'numeric' 
                })}
              </span>
              <span className=\"flex items-center text-sm text-gray-500\">
                <Eye className=\"w-4 h-4 mr-1\" />
                {article.views_count} views
              </span>
            </div>

            {/* Title */}
            <h1 className=\"text-4xl font-bold text-gray-900 mb-4\">{article.title}</h1>

            {/* Author */}
            <div className=\"flex items-center space-x-3 pb-6 mb-6 border-b\">
              <div className=\"w-12 h-12 bg-blue-600 rounded-full flex items-center justify-center\">
                <User className=\"w-6 h-6 text-white\" />
              </div>
              <div>
                <p className=\"font-semibold text-gray-900\">{article.author_name}</p>
                <p className=\"text-sm text-gray-600 capitalize\">
                  {article.author_type}
                  {article.author_specialty && ` • ${article.author_specialty}`}
                </p>
              </div>
            </div>

            {/* Featured Image */}
            {article.image_url && (
              <img 
                src={article.image_url} 
                alt={article.title}
                className=\"w-full rounded-lg mb-8 shadow-lg\"
              />
            )}

            {/* Summary */}
            <div className=\"bg-blue-50 border-l-4 border-blue-600 p-4 mb-8\">
              <p className=\"text-lg text-gray-700 italic\">{article.summary}</p>
            </div>

            {/* Content */}
            <div className=\"prose prose-lg max-w-none\">
              <div className=\"whitespace-pre-wrap font-serif leading-relaxed text-gray-800\">
                {article.content}
              </div>
            </div>

            {/* Tags */}
            {article.tags && article.tags.length > 0 && (
              <div className=\"mt-8 pt-6 border-t\">
                <h3 className=\"text-sm font-semibold text-gray-700 mb-3\">Tags</h3>
                <div className=\"flex flex-wrap gap-2\">
                  {article.tags.map((tag, idx) => (
                    <Badge key={idx} variant=\"outline\" className=\"text-sm\">
                      {tag}
                    </Badge>
                  ))}
                </div>
              </div>
            )}
          </article>
        </div>
      </div>
    );
  }

  // Articles Listing View
  return (
    <div className=\"min-h-screen bg-gray-50\">
      <header className=\"bg-white border-b border-gray-100 sticky top-0 z-50 shadow-sm\">
        <div className=\"max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-4\">
          <div className=\"flex items-center justify-between\">
            <div className=\"flex items-center space-x-2 cursor-pointer\" onClick={() => navigate('/')}>
              <div className=\"w-10 h-10 bg-blue-600 rounded-lg flex items-center justify-center\">
                <Stethoscope className=\"w-6 h-6 text-white\" />
              </div>
              <span className=\"text-2xl font-bold text-gray-900\">HealthRadar</span>
            </div>
            <Button onClick={() => navigate('/')}>
              <ArrowLeft className=\"w-4 h-4 mr-2\" />
              Home
            </Button>
          </div>
        </div>
      </header>

      <div className=\"max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-12\">
        {/* Header */}
        <div className=\"text-center mb-12\">
          <h1 className=\"text-4xl font-bold text-gray-900 mb-4\">Read & Stay Well</h1>
          <p className=\"text-xl text-gray-600 max-w-3xl mx-auto\">
            Expert health articles and tips from verified medical professionals
          </p>
        </div>

        {/* Category Filter */}
        <div className=\"mb-8 flex items-center justify-between\">
          <div className=\"flex items-center space-x-2\">
            <FileText className=\"w-5 h-5 text-gray-600\" />
            <span className=\"text-gray-700 font-medium\">{articles.length} articles</span>
          </div>
          <Select value={categoryFilter} onValueChange={setCategoryFilter}>
            <SelectTrigger className=\"w-64\">
              <SelectValue placeholder=\"Filter by category\" />
            </SelectTrigger>
            <SelectContent>
              {categories.map((cat) => (
                <SelectItem key={cat} value={cat}>{cat}</SelectItem>
              ))}
            </SelectContent>
          </Select>
        </div>

        {/* Articles Grid */}
        {loading ? (
          <div className=\"flex items-center justify-center py-20\">
            <div className=\"animate-spin rounded-full h-12 w-12 border-b-2 border-blue-600\"></div>
          </div>
        ) : articles.length === 0 ? (
          <Card>
            <CardContent className=\"text-center py-20\">
              <FileText className=\"w-16 h-16 text-gray-400 mx-auto mb-4\" />
              <h3 className=\"text-xl font-semibold text-gray-900 mb-2\">No articles yet</h3>
              <p className=\"text-gray-600\">Check back soon for health articles from our experts</p>
            </CardContent>
          </Card>
        ) : (
          <div className=\"grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6\">
            {articles.map((article) => (
              <Card 
                key={article.id} 
                className=\"hover:shadow-lg transition-shadow cursor-pointer\"
                onClick={() => navigate(`/articles/${article.id}`)}
              >
                {article.image_url && (
                  <img 
                    src={article.image_url} 
                    alt={article.title}
                    className=\"w-full h-48 object-cover rounded-t-lg\"
                  />
                )}
                <CardHeader>
                  <div className=\"flex items-center justify-between mb-2\">
                    <Badge className=\"capitalize\">{article.category}</Badge>
                    <span className=\"flex items-center text-xs text-gray-500\">
                      <Eye className=\"w-3 h-3 mr-1\" />
                      {article.views_count || 0}
                    </span>
                  </div>
                  <CardTitle className=\"text-xl line-clamp-2\">{article.title}</CardTitle>
                  <CardDescription className=\"line-clamp-2\">{article.summary}</CardDescription>
                </CardHeader>
                <CardContent>
                  <div className=\"flex items-center justify-between text-sm\">
                    <div className=\"flex items-center space-x-2 text-gray-600\">
                      <User className=\"w-4 h-4\" />
                      <span>{article.author_name}</span>
                    </div>
                    <div className=\"flex items-center space-x-1 text-gray-500\">
                      <Calendar className=\"w-4 h-4\" />
                      <span>{new Date(article.published_at || article.created_at).toLocaleDateString()}</span>
                    </div>
                  </div>
                </CardContent>
              </Card>
            ))}
          </div>
        )}
      </div>
    </div>
  );
};

export default ArticlesPage;
