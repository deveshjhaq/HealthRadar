import React, { useState, useEffect } from 'react';
import axios from 'axios';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import { Textarea } from '@/components/ui/textarea';
import { Badge } from '@/components/ui/badge';
import { Dialog, DialogContent, DialogDescription, DialogHeader, DialogTitle, DialogTrigger } from '@/components/ui/dialog';
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from '@/components/ui/select';
import { API } from '@/App';
import { toast } from 'sonner';
import { FileText, Plus, Eye, Clock, CheckCircle, XCircle, AlertCircle } from 'lucide-react';

const ArticlePublisher = () => {
  const [articles, setArticles] = useState([]);
  const [loading, setLoading] = useState(false);
  const [showDialog, setShowDialog] = useState(false);
  
  const [articleData, setArticleData] = useState({
    title: '',
    summary: '',
    content: '',
    category: '',
    image_url: '',
    tags: ''
  });

  const categories = [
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
    fetchMyArticles();
  }, []);

  const fetchMyArticles = async () => {
    try {
      setLoading(true);
      const response = await axios.get(`${API}/articles/my-articles/list`);
      setArticles(response.data);
    } catch (error) {
      console.error('Failed to fetch articles:', error);
    } finally {
      setLoading(false);
    }
  };

  const handleSubmit = async () => {
    if (!articleData.title || !articleData.summary || !articleData.content || !articleData.category) {
      toast.error('Please fill all required fields');
      return;
    }

    try {
      const tags = articleData.tags ? articleData.tags.split(',').map(t => t.trim()) : [];
      
      await axios.post(`${API}/articles`, {
        ...articleData,
        tags
      });

      toast.success('Article submitted for review!');
      setShowDialog(false);
      setArticleData({
        title: '',
        summary: '',
        content: '',
        category: '',
        image_url: '',
        tags: ''
      });
      fetchMyArticles();
    } catch (error) {
      toast.error(error.response?.data?.detail || 'Failed to submit article');
    }
  };

  const getStatusIcon = (status) => {
    switch (status) {
      case 'approved':
        return <CheckCircle className="w-5 h-5 text-green-600" />;
      case 'rejected':
        return <XCircle className="w-5 h-5 text-red-600" />;
      default:
        return <Clock className="w-5 h-5 text-yellow-600" />;
    }
  };

  const getStatusBadge = (status) => {
    switch (status) {
      case 'approved':
        return <Badge variant="success">Approved</Badge>;
      case 'rejected':
        return <Badge variant="destructive">Rejected</Badge>;
      default:
        return <Badge variant="secondary">Pending Review</Badge>;
    }
  };

  return (
    <Card>
      <CardHeader>
        <div className=\"flex items-center justify-between\">
          <div>
            <CardTitle className=\"flex items-center\">
              <FileText className=\"w-5 h-5 mr-2 text-blue-600\" />
              Health Articles
            </CardTitle>
            <CardDescription>Publish health articles and educate patients</CardDescription>
          </div>
          <Dialog open={showDialog} onOpenChange={setShowDialog}>
            <DialogTrigger asChild>
              <Button>
                <Plus className=\"w-4 h-4 mr-2\" />
                Publish Article
              </Button>
            </DialogTrigger>
            <DialogContent className=\"max-w-3xl max-h-[90vh] overflow-y-auto\">
              <DialogHeader>
                <DialogTitle>Publish Health Article</DialogTitle>
                <DialogDescription>
                  Share your medical knowledge and help patients stay informed
                </DialogDescription>
              </DialogHeader>
              <div className=\"space-y-4\">
                <div>
                  <Label>Title *</Label>
                  <Input
                    value={articleData.title}
                    onChange={(e) => setArticleData({...articleData, title: e.target.value})}
                    placeholder=\"e.g., 10 Tips for Healthy Heart\"
                  />
                </div>
                <div>
                  <Label>Summary * (Short description)</Label>
                  <Textarea
                    value={articleData.summary}
                    onChange={(e) => setArticleData({...articleData, summary: e.target.value})}
                    placeholder=\"Brief overview of the article (150-200 characters)\"
                    rows={2}
                  />
                  <p className=\"text-xs text-gray-500 mt-1\">{articleData.summary.length} characters</p>
                </div>
                <div>
                  <Label>Category *</Label>
                  <Select value={articleData.category} onValueChange={(val) => setArticleData({...articleData, category: val})}>
                    <SelectTrigger>
                      <SelectValue placeholder=\"Select category\" />
                    </SelectTrigger>
                    <SelectContent>
                      {categories.map((cat) => (
                        <SelectItem key={cat} value={cat}>{cat}</SelectItem>
                      ))}
                    </SelectContent>
                  </Select>
                </div>
                <div>
                  <Label>Content * (Full article)</Label>
                  <Textarea
                    value={articleData.content}
                    onChange={(e) => setArticleData({...articleData, content: e.target.value})}
                    placeholder=\"Write your article content here...\"
                    rows={10}
                    className=\"font-serif\"
                  />
                  <p className=\"text-xs text-gray-500 mt-1\">{articleData.content.length} characters</p>
                </div>
                <div>
                  <Label>Featured Image URL (Optional)</Label>
                  <Input
                    value={articleData.image_url}
                    onChange={(e) => setArticleData({...articleData, image_url: e.target.value})}
                    placeholder=\"https://example.com/image.jpg\"
                  />
                </div>
                <div>
                  <Label>Tags (Optional)</Label>
                  <Input
                    value={articleData.tags}
                    onChange={(e) => setArticleData({...articleData, tags: e.target.value})}
                    placeholder=\"diabetes, heart health, nutrition (comma-separated)\"
                  />
                </div>
                <Button onClick={handleSubmit} className=\"w-full\">
                  Submit for Review
                </Button>
                <p className=\"text-xs text-gray-500 text-center\">
                  Your article will be reviewed by admin before publishing
                </p>
              </div>
            </DialogContent>
          </Dialog>
        </div>
      </CardHeader>
      <CardContent>
        {loading ? (
          <div className=\"text-center py-8\">
            <div className=\"animate-spin rounded-full h-8 w-8 border-b-2 border-blue-600 mx-auto\"></div>
          </div>
        ) : articles.length === 0 ? (
          <div className=\"text-center py-8\">
            <FileText className=\"w-12 h-12 text-gray-400 mx-auto mb-4\" />
            <p className=\"text-gray-600 mb-4\">No articles yet</p>
            <Button onClick={() => setShowDialog(true)}>
              <Plus className=\"w-4 h-4 mr-2\" />
              Publish Your First Article
            </Button>
          </div>
        ) : (
          <div className=\"space-y-4\">
            {articles.map((article) => (
              <Card key={article.id} className=\"border-l-4 border-l-blue-500\">
                <CardContent className=\"p-4\">
                  <div className=\"flex items-start justify-between\">
                    <div className=\"flex items-start space-x-3 flex-1\">
                      {getStatusIcon(article.status)}
                      <div className=\"flex-1 min-w-0\">
                        <div className=\"flex items-center space-x-2 mb-2\">
                          <h3 className=\"font-semibold text-lg\">{article.title}</h3>
                          {getStatusBadge(article.status)}
                        </div>
                        <p className=\"text-sm text-gray-600 mb-2\">{article.summary}</p>
                        <div className=\"flex items-center space-x-4 text-xs text-gray-500\">
                          <Badge variant=\"outline\" className=\"capitalize\">{article.category}</Badge>
                          <span className=\"flex items-center\">
                            <Eye className=\"w-3 h-3 mr-1\" />
                            {article.views_count || 0} views
                          </span>
                          <span>Created: {new Date(article.created_at).toLocaleDateString()}</span>
                        </div>
                        {article.status === 'rejected' && article.rejection_reason && (
                          <div className=\"mt-3 p-3 bg-red-50 border border-red-200 rounded\">
                            <div className=\"flex items-start space-x-2\">
                              <AlertCircle className=\"w-4 h-4 text-red-600 mt-0.5\" />
                              <div>
                                <p className=\"text-sm font-semibold text-red-900\">Rejection Reason:</p>
                                <p className=\"text-sm text-red-700\">{article.rejection_reason}</p>
                              </div>
                            </div>
                          </div>
                        )}
                        {article.status === 'approved' && article.published_at && (
                          <div className=\"mt-2 text-xs text-green-600\">
                            ✓ Published on {new Date(article.published_at).toLocaleDateString()}
                          </div>
                        )}
                      </div>
                    </div>
                  </div>
                </CardContent>
              </Card>
            ))}
          </div>
        )}
      </CardContent>
    </Card>
  );
};

export default ArticlePublisher;
